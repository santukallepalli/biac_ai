import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { RoadtaxFormComponent } from './roadtax-form.component';

describe('RoadtaxFormComponent', () => {
  let component: RoadtaxFormComponent;
  let fixture: ComponentFixture<RoadtaxFormComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ RoadtaxFormComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RoadtaxFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
