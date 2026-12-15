import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { RoadtaxListComponent } from './roadtax-list.component';

describe('RoadtaxListComponent', () => {
  let component: RoadtaxListComponent;
  let fixture: ComponentFixture<RoadtaxListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ RoadtaxListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RoadtaxListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
