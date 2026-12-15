import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { InspectionheadersComponent } from './inspectionheaders.component';

describe('InspectionheadersComponent', () => {
  let component: InspectionheadersComponent;
  let fixture: ComponentFixture<InspectionheadersComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ InspectionheadersComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InspectionheadersComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
