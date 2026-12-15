import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { RoadtaxFormEditComponent } from './roadtax-form-edit.component';

describe('RoadtaxFormEditComponent', () => {
  let component: RoadtaxFormEditComponent;
  let fixture: ComponentFixture<RoadtaxFormEditComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ RoadtaxFormEditComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RoadtaxFormEditComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
